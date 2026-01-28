package com.example.SpringBatch.config;

import com.example.SpringBatch.dto.Product;
import com.example.SpringBatch.dto.ProductFieldSetMapper;
import com.example.SpringBatch.dto.ProductItemPreparedStatementSetter;
import com.example.SpringBatch.dto.ProductRowMapper;
import com.example.SpringBatch.reader.ProductNameItemReader;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.configuration.annotation.EnableBatchProcessing;
import org.springframework.batch.core.configuration.annotation.JobBuilderFactory;
import org.springframework.batch.core.configuration.annotation.StepBuilderFactory;
import org.springframework.batch.item.ItemReader;
import org.springframework.batch.item.ItemWriter;
import org.springframework.batch.item.database.BeanPropertyItemSqlParameterSourceProvider;
import org.springframework.batch.item.database.JdbcBatchItemWriter;
import org.springframework.batch.item.database.JdbcCursorItemReader;
import org.springframework.batch.item.database.JdbcPagingItemReader;
import org.springframework.batch.item.database.support.SqlPagingQueryProviderFactoryBean;
import org.springframework.batch.item.file.FlatFileItemReader;
import org.springframework.batch.item.file.FlatFileItemWriter;
import org.springframework.batch.item.file.mapping.DefaultLineMapper;
import org.springframework.batch.item.file.transform.BeanWrapperFieldExtractor;
import org.springframework.batch.item.file.transform.DelimitedLineAggregator;
import org.springframework.batch.item.file.transform.DelimitedLineTokenizer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.FileSystemResource;

import javax.sql.DataSource;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Configuration
@EnableBatchProcessing
public class ChunckBatchConfiguration {

    @Autowired
    public JobBuilderFactory jobBuilderFactory;

    @Autowired
    public StepBuilderFactory stepBuilderFactory;

    @Autowired
    public DataSource dataSource;

    @Bean
    public ItemReader<String> itemReader() {
        List<String> products = new ArrayList<>();
        products.add("Product-1");
        products.add("Product-2");
        products.add("Product-3");
        products.add("Product-4");
        products.add("Product-5");
        products.add("Product-6");
        products.add("Product-7");
        products.add("Product-8");
        return new ProductNameItemReader(products);
    }

    @Bean
    public ItemReader<Product> flatFileItemReader() {
        FlatFileItemReader<Product> reader = new FlatFileItemReader<>();
        reader.setLinesToSkip(1);
        reader.setResource(new ClassPathResource("/data/Product_Details.csv"));

        DefaultLineMapper<Product> lineMapper = new DefaultLineMapper<>(); //map a single line from the file to a Product object
        DelimitedLineTokenizer lineTokenizer = new DelimitedLineTokenizer(); // will take a line and break it into different fields
        lineTokenizer.setNames("product_id", "product_name", "product_category", "product_price");
        lineMapper.setLineTokenizer(lineTokenizer);
        lineMapper.setFieldSetMapper(new ProductFieldSetMapper());
        reader.setLineMapper(lineMapper);
        return reader; // Placeholder
    }

    @Bean
    public ItemReader<Product> jdbcCursorItemReader() {
        JdbcCursorItemReader<Product> reader = new JdbcCursorItemReader<>();
        reader.setDataSource(dataSource);
        reader.setSql("select * from PRODUCT_DETAILS order by product_id");
        reader.setRowMapper(new ProductRowMapper());
        return reader;
    }

    @Bean
    public ItemReader<Product> jdbcPagingItemReader() throws Exception {
        JdbcPagingItemReader<Product> reader = new JdbcPagingItemReader<>();
        reader.setDataSource(dataSource);

        SqlPagingQueryProviderFactoryBean factoryBean = new SqlPagingQueryProviderFactoryBean();
        factoryBean.setDataSource(dataSource);
        factoryBean.setSelectClause("select product_id, product_name, product_category, product_price");
        factoryBean.setFromClause(" from PRODUCT_DETAILS");
        factoryBean.setSortKey("product_id");

        reader.setQueryProvider(factoryBean.getObject());
        reader.setRowMapper(new ProductRowMapper());
        reader.setPageSize(2);
        return reader;
    }

    public ItemWriter<Product> flatFileItemWriter() {
        FlatFileItemWriter<Product> itemWriter = new FlatFileItemWriter<>();
        itemWriter.setResource(new FileSystemResource("src/main/resources/data/Product_Details_Output.csv"));

        DelimitedLineAggregator<Product> lineAggregator = new DelimitedLineAggregator<>();
        lineAggregator.setDelimiter(",");

        BeanWrapperFieldExtractor<Product> fieldExtractor = new BeanWrapperFieldExtractor<>();
        fieldExtractor.setNames(new String[]{"productId", "productName", "productCategory", "productPrice"});

        lineAggregator.setFieldExtractor(fieldExtractor);
        itemWriter.setLineAggregator(lineAggregator);
        return itemWriter;
    }

    public JdbcBatchItemWriter<Product> jdbcBatchItemWriter() {

        JdbcBatchItemWriter<Product> itemWriter = new JdbcBatchItemWriter<>();
        itemWriter.setDataSource(dataSource);
        itemWriter.setSql("insert into PRODUCT_DETAILS values (:productId, :productName, :productCategory, :productPrice)");
       // itemWriter.setItemPreparedStatementSetter(new ProductItemPreparedStatementSetter());
        itemWriter.setItemSqlParameterSourceProvider(new BeanPropertyItemSqlParameterSourceProvider<>());
        //itemWriter.afterPropertiesSet();
        return itemWriter;
    }

    @Bean
    public Step step1() {
        return this.stepBuilderFactory.get("chunk-step")
                .<String, String>chunk(3)
                .reader(itemReader())
                .writer(new ItemWriter<String>() {
                    @Override
                    public void write(List<? extends String> items) throws Exception {
                        System.out.println("Chunk processing Start");
                        items.forEach(System.out::println);
                        System.out.println("Chunk processing End");
                    }
                })
                .build();
    }

    @Bean
    public Step step2() throws Exception {
        return this.stepBuilderFactory.get("chunk-step")
                .<Product, Product>chunk(3)
                .reader(flatFileItemReader())
              //  .reader(jdbcCursorItemReader())
               // .reader(jdbcPagingItemReader())
//                .writer(new ItemWriter<Product>() {
//                    @Override
//                    public void write(List<? extends Product> items) throws Exception {
//                        System.out.println("Chunk processing Start");
//                        items.forEach(System.out::println);
//                        System.out.println("Chunk processing End");
//                    }
//                })
               // .writer(flatFileItemWriter())
                .writer(jdbcBatchItemWriter())
                .build();
    }

    @Bean
    public Job firstJob() throws Exception {
        return this.jobBuilderFactory.get("job1")
               // .start(step1())
                .start(step2())
                .build();
    }
}
